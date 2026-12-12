package org.example.experiments.dsa.graph;

public interface NetFlowGraphEdge extends WeightedGraphEdge {
    void setWeight(double weight);

    void setResidual(NetFlowEdge residual);

    double flow();

    double remainingCapacity();

    void augment(double bottleNeck);

    double originalCost();
}
